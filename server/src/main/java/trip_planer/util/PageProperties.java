package trip_planer.util;

public final class PageProperties {
    public static final int PAGE_SIZE = 10;
    public static final int PAGE_DEFAULT = 0;

    public static int getPage(Integer requestPage){
        if(requestPage != null && requestPage > 0){
            // the page starts from 0
            return requestPage - 1;
        }else {
           return PageProperties.PAGE_DEFAULT;
        }
    }
}
