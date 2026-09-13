package runova.com.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import runova.com.R;

/**
 * V1 - Custom adapter for Gender spinner
 * Styled with blue background and white text per design spec
 * 
 * @version 1.0
 */
public class GenderAdapter_v1 extends ArrayAdapter<String> {
    
    private final Context context;
    private final String[] items;
    
    public GenderAdapter_v1(@NonNull Context context, String[] items) {
        super(context, android.R.layout.simple_spinner_item, items);
        this.context = context;
        this.items = items;
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }
    
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        TextView textView = (TextView) super.getView(position, convertView, parent);
        textView.setTextColor(context.getResources().getColor(R.color.white, null));
        return textView;
    }
    
    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        TextView textView = (TextView) super.getDropDownView(position, convertView, parent);
        textView.setTextColor(context.getResources().getColor(R.color.white, null));
        textView.setBackgroundColor(context.getResources().getColor(R.color.input_bg, null));
        textView.setPadding(32, 24, 32, 24);
        return textView;
    }
}
